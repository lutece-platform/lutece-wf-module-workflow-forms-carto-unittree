/*
 * Copyright (c) 2002-2025, City of Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */

package fr.paris.lutece.plugins.workflow.modules.formscarto.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map.Entry;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.geojson.GeoJsonReader;

import fr.paris.lutece.api.user.User;
import fr.paris.lutece.plugins.carto.business.DataLayer;
import fr.paris.lutece.plugins.carto.business.DataLayerHome;
import fr.paris.lutece.plugins.forms.business.FormQuestionResponse;
import fr.paris.lutece.plugins.forms.business.FormQuestionResponseHome;
import fr.paris.lutece.plugins.forms.business.FormResponse;
import fr.paris.lutece.plugins.forms.business.FormResponseHome;
import fr.paris.lutece.plugins.forms.business.Question;
import fr.paris.lutece.plugins.forms.service.FormResponseService;
import fr.paris.lutece.plugins.genericattributes.business.Field;
import fr.paris.lutece.plugins.genericattributes.business.FieldHome;
import fr.paris.lutece.plugins.genericattributes.business.Response;
import fr.paris.lutece.plugins.genericattributes.service.entrytype.IEntryTypeService;
import fr.paris.lutece.plugins.search.solr.business.SolrSearchEngine;
import fr.paris.lutece.plugins.search.solr.business.SolrSearchResult;
import fr.paris.lutece.plugins.search.solr.indexer.SolrItem;
import fr.paris.lutece.plugins.workflow.modules.forms.service.task.IEditFormResponseTaskService;
import fr.paris.lutece.plugins.workflow.modules.formscarto.business.EditFormsCartoUnitTree;
import fr.paris.lutece.plugins.workflow.modules.formscarto.business.FormsCartoTaskConfig;
import fr.paris.lutece.plugins.workflowcore.service.config.ITaskConfigService;
import fr.paris.lutece.plugins.workflowcore.service.task.SimpleTask;
import fr.paris.lutece.portal.service.i18n.I18nService;
import fr.paris.lutece.portal.service.util.AppLogService;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Workflow task that answers the unit question of a form response with the unit whose map layer contains the position given in the response
 */
@Dependent
@Named( "workflow-formscarto.formsCartoTask" )
public class FormsCartoTask extends SimpleTask
{
    private static final String MESSAGE_TASK_TITLE = "module.workflow.formscarto.service.taskTitle";
    private static final String GEOJSON_COORDINATES = "coordinates";
    private static final String SOLR_FIELD_DATA_LAYER = "DataLayer_text";
    private static final String SOLR_QUERY_ALL = "*:*";
    private static final int SOLR_MAX_RESULTS = 100;

    @Inject
    @Named( FormsCartoTaskService.BEAN_NAME )
    private ITaskConfigService _taskConfigService;
    @Inject
    private IEditFormResponseTaskService _editFormResponseTaskService;
    @Inject
    private FormResponseService _formResponseService;
    @Inject
    private SolrSearchEngine _solrSearchEngine;

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTitle( Locale locale )
    {
        return I18nService.getLocalizedString( MESSAGE_TASK_TITLE, locale );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void doRemoveConfig( )
    {
        _taskConfigService.remove( getId( ) );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean processTaskWithResult( int nIdResource, String strResourceType, int nIdResourceHistory, HttpServletRequest request, Locale locale,
            User user )
    {
        FormsCartoTaskConfig config = _taskConfigService.findByPrimaryKey( getId( ) );

        if ( config == null || config.getQuestionListLayerCarto( ) == null || config.getQuestionListValueClosed( ) == null
                || config.getQuestionUnitTree( ) == null )
        {
            return true;
        }

        FormResponse formResponse = FormResponseHome.findByPrimaryKey( nIdResource );

        if ( formResponse == null )
        {
            return false;
        }

        String strPosition = null;
        String strListValue = null;

        for ( FormQuestionResponse formQuestionResponse : FormQuestionResponseHome.getFormQuestionResponseListByFormResponse( formResponse.getId( ) ) )
        {
            for ( Response response : formQuestionResponse.getEntryResponse( ) )
            {
                if ( StringUtils.contains( response.getResponseValue( ), GEOJSON_COORDINATES ) )
                {
                    strPosition = response.getResponseValue( );
                }

                if ( StringUtils.equals( response.getEntry( ).getCode( ), config.getQuestionListValueClosed( ).getCode( ) ) )
                {
                    strListValue = response.getResponseValue( );
                }
            }
        }

        String strUnit = findUnit( config.getListEditFormsCartoUnitTree( ), strListValue, strPosition );

        if ( strUnit != null )
        {
            saveUnit( formResponse, config.getQuestionUnitTree( ), strUnit );
        }

        return true;
    }

    /**
     * Finds the unit in charge of a position, for a value of the list
     *
     * @param listAssignments
     *            the assignments of the configuration
     * @param strListValue
     *            the value of the list given in the response
     * @param strPosition
     *            the position given in the response (GeoJSON)
     * @return the unit, or null if no assignment matches
     */
    private String findUnit( List<EditFormsCartoUnitTree> listAssignments, String strListValue, String strPosition )
    {
        String strUnit = null;

        if ( strListValue == null || strPosition == null )
        {
            return strUnit;
        }

        for ( EditFormsCartoUnitTree assignment : listAssignments )
        {
            if ( strListValue.equals( assignment.getFieldValueForms( ) )
                    && isInOneOf( strPosition, getLayerGeometries( Integer.parseInt( assignment.getFieldCartoLayer( ) ) ) ) )
            {
                strUnit = assignment.getFieldUnittree( );
            }
        }

        return strUnit;
    }

    /**
     * Gets the geometries indexed for a layer
     *
     * @param nIdDataLayer
     *            the layer id
     * @return the geometries (GeoJSON)
     */
    private List<String> getLayerGeometries( int nIdDataLayer )
    {
        Optional<DataLayer> dataLayer = DataLayerHome.findByPrimaryKey( nIdDataLayer );

        if ( dataLayer.isEmpty( ) )
        {
            return Collections.emptyList( );
        }

        String [ ] facetQueries = {
                "(" + SOLR_FIELD_DATA_LAYER + ":" + dataLayer.get( ).getSolrTag( ) + ")"
        };
        List<String> listGeometries = new ArrayList<>( );

        for ( SolrSearchResult result : _solrSearchEngine.getGeolocSearchResults( SOLR_QUERY_ALL, facetQueries, SOLR_MAX_RESULTS ) )
        {
            for ( Entry<String, Object> field : result.getDynamicFields( ).entrySet( ) )
            {
                if ( field.getKey( ).endsWith( SolrItem.DYNAMIC_GEOJSON_FIELD_SUFFIX ) && field.getValue( ) != null )
                {
                    listGeometries.add( (String) field.getValue( ) );
                }
            }
        }

        return listGeometries;
    }

    /**
     * Tells if a position is inside at least one geometry
     *
     * @param strPosition
     *            the position (GeoJSON)
     * @param listGeometries
     *            the geometries (GeoJSON)
     * @return true if one of the geometries contains the position
     */
    static boolean isInOneOf( String strPosition, List<String> listGeometries )
    {
        Geometry position = readGeometry( strPosition );

        if ( position == null )
        {
            return false;
        }

        return listGeometries.stream( ).map( FormsCartoTask::readGeometry ).anyMatch( geometry -> geometry != null && geometry.contains( position ) );
    }

    /**
     * Reads a GeoJSON geometry
     *
     * @param strGeoJson
     *            the GeoJSON
     * @return the geometry, or null if it cannot be read
     */
    private static Geometry readGeometry( String strGeoJson )
    {
        try
        {
            return new GeoJsonReader( ).read( strGeoJson );
        }
        catch( ParseException | RuntimeException e )
        {
            AppLogService.error( "Workflow formscarto : a GeoJSON geometry cannot be read and is ignored", e );
            return null;
        }
    }

    /**
     * Saves the unit as the answer of the unit question
     *
     * @param formResponse
     *            the form response
     * @param question
     *            the unit question
     * @param strUnit
     *            the unit
     */
    private void saveUnit( FormResponse formResponse, Question question, String strUnit )
    {
        Field fieldUnit = null;

        for ( Field field : FieldHome.getFieldListByIdEntry( question.getIdEntry( ) ) )
        {
            if ( IEntryTypeService.FIELD_ANSWER_CHOICE.equals( field.getCode( ) ) && strUnit.equals( field.getValue( ) ) )
            {
                fieldUnit = field;
            }
        }

        Response response = new Response( );
        response.setEntry( question.getEntry( ) );
        response.setResponseValue( strUnit );
        response.setField( fieldUnit );

        FormQuestionResponse formQuestionResponse = new FormQuestionResponse( );
        formQuestionResponse.setQuestion( question );
        formQuestionResponse.setIdStep( question.getIdStep( ) );
        formQuestionResponse.setIdFormResponse( formResponse.getId( ) );
        formQuestionResponse.setEntryResponse( Arrays.asList( response ) );

        _editFormResponseTaskService.saveResponses( formResponse, Arrays.asList( formQuestionResponse ) );
        _formResponseService.saveFormResponse( formResponse );
    }
}
