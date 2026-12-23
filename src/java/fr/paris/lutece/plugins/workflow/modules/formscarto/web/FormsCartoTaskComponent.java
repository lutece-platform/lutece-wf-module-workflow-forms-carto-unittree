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

package fr.paris.lutece.plugins.workflow.modules.formscarto.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import fr.paris.lutece.plugins.carto.business.DataLayer;
import fr.paris.lutece.plugins.carto.business.DataLayerMapTemplateHome;
import fr.paris.lutece.plugins.forms.business.FormHome;
import fr.paris.lutece.plugins.forms.business.Question;
import fr.paris.lutece.plugins.forms.business.QuestionHome;
import fr.paris.lutece.plugins.forms.business.StepHome;
import fr.paris.lutece.plugins.genericattributes.business.Field;
import fr.paris.lutece.plugins.genericattributes.service.entrytype.IEntryTypeService;
import fr.paris.lutece.plugins.workflow.modules.formscarto.business.EditFormsCartoUnitTree;
import fr.paris.lutece.plugins.workflow.modules.formscarto.business.EditFormsCartoUnitTreeHome;
import fr.paris.lutece.plugins.workflow.modules.formscarto.business.FormsCartoTaskConfig;
import fr.paris.lutece.plugins.workflow.modules.formscarto.service.FormsCartoTaskService;
import fr.paris.lutece.plugins.workflow.web.task.NoFormTaskComponent;
import fr.paris.lutece.plugins.workflowcore.business.task.ITaskType;
import fr.paris.lutece.plugins.workflowcore.service.config.ITaskConfigService;
import fr.paris.lutece.plugins.workflowcore.service.task.ITask;
import fr.paris.lutece.portal.service.template.AppTemplateService;
import fr.paris.lutece.util.ReferenceList;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Back office component of the forms carto task
 */
@ApplicationScoped
@Named( "workflow-formscarto.formsCartoTaskComponent" )
public class FormsCartoTaskComponent extends NoFormTaskComponent
{
    // Templates
    private static final String TEMPLATE_TASK_CONFIG = "admin/plugins/workflow/modules/formscarto/task_formscarto_config.html";

    // Markers
    private static final String MARK_LIST_FORM = "lstForms";
    private static final String MARK_LIST_STEP = "list_step";
    private static final String MARK_LIST_QUESTION = "question_list";
    private static final String MARK_LIST_QUESTION_CARTO = "question_list_carto";
    private static final String MARK_LIST_QUESTION_UNITTREE = "question_list_unittree";
    private static final String MARK_LIST_VALUE = "list_value_carto";
    private static final String MARK_LIST_DATA_LAYER = "list_datalayer";
    private static final String MARK_LIST_UNITTREE = "list_unittree_carto";
    private static final String MARK_LIST_ASSIGNMENTS = "lst_carto_forms_unittree";
    private static final String MARK_ID_FORM = "id_form";
    private static final String MARK_ID_STEP = "id_step";
    private static final String MARK_ID_QUESTION = "id_question";
    private static final String MARK_ID_QUESTION_CARTO = "id_question_carto";
    private static final String MARK_ID_QUESTION_UNITTREE = "id_question_unittree";

    // Parameters
    private static final String PARAMETER_ACTION = "apply";
    private static final String PARAMETER_FORM = "form_select";
    private static final String PARAMETER_STEP = "step_select";
    private static final String PARAMETER_QUESTION = "question_select";
    private static final String PARAMETER_QUESTION_CARTO = "question_select_carto";
    private static final String PARAMETER_QUESTION_UNITTREE = "question_select_unittree";
    private static final String PARAMETER_VALUE = "value_select_carto";
    private static final String PARAMETER_DATA_LAYER = "layer_select_carto";
    private static final String PARAMETER_UNITTREE = "layer_select_unittree";

    // Actions
    private static final String ACTION_SELECT_FORM = "select_form_config";
    private static final String ACTION_SELECT_STEP = "select_step_config";
    private static final String ACTION_SELECT_QUESTION = "select_question_config";
    private static final String ACTION_SELECT_QUESTION_CARTO = "select_question_config_carto";
    private static final String ACTION_SELECT_QUESTION_UNITTREE = "select_question_config_unittree";
    private static final String ACTION_ADD_ASSIGNMENT = "select_affectation";
    private static final String ACTION_REMOVE_ASSIGNMENT_PREFIX = "delete_affectation_";

    private static final String GEOMETRY_TYPE_POLYGON = "Polygon";
    private static final int ID_NONE = -1;

    /**
     * Constructor required by the CDI proxy
     */
    FormsCartoTaskComponent( )
    {
        super( );
    }

    /**
     * Constructor
     *
     * @param taskType
     *            the task type
     * @param taskConfigService
     *            the configuration service
     */
    @Inject
    public FormsCartoTaskComponent( @Named( "workflow-formscarto.formsCartoTypeTask" ) ITaskType taskType,
            @Named( FormsCartoTaskService.BEAN_NAME ) ITaskConfigService taskConfigService )
    {
        setTaskType( taskType );
        setTaskConfigService( taskConfigService );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDisplayConfigForm( HttpServletRequest request, Locale locale, ITask task )
    {
        FormsCartoTaskConfig config = getTaskConfigService( ).findByPrimaryKey( task.getId( ) );
        Map<String, Object> model = new HashMap<>( );
        model.put( MARK_LIST_FORM, FormHome.getFormsReferenceList( ) );

        if ( config != null )
        {
            fillModel( model, config );
        }

        return AppTemplateService.getTemplate( TEMPLATE_TASK_CONFIG, locale, model ).getHtml( );
    }

    /**
     * Adds the elements of an existing configuration to the model
     *
     * @param model
     *            the model
     * @param config
     *            the configuration
     */
    private void fillModel( Map<String, Object> model, FormsCartoTaskConfig config )
    {
        if ( config.getForm( ) != null )
        {
            model.put( MARK_ID_FORM, config.getForm( ).getId( ) );
            model.put( MARK_LIST_STEP, StepHome.getStepReferenceListByForm( config.getForm( ).getId( ) ) );
        }

        if ( config.getStep( ) != null )
        {
            int nIdStep = config.getStep( ).getId( );
            model.put( MARK_ID_STEP, nIdStep );
            model.put( MARK_LIST_QUESTION, getQuestionReferenceList( nIdStep, false ) );
            model.put( MARK_LIST_QUESTION_CARTO, getQuestionReferenceList( nIdStep, false ) );
            model.put( MARK_LIST_QUESTION_UNITTREE, getQuestionReferenceList( nIdStep, true ) );
        }

        // the lists of the assignments are always given, possibly empty: the template displays them as soon as two questions are chosen
        model.put( MARK_LIST_VALUE, getAnswerChoiceReferenceList( config.getQuestionListValueClosed( ) ) );
        model.put( MARK_LIST_DATA_LAYER, getDataLayerReferenceList( config.getQuestionListLayerCarto( ) ) );
        model.put( MARK_LIST_UNITTREE, getAnswerChoiceReferenceList( config.getQuestionUnitTree( ) ) );
        model.put( MARK_LIST_ASSIGNMENTS, config.getListEditFormsCartoUnitTree( ) );

        if ( config.getQuestionListValueClosed( ) != null )
        {
            model.put( MARK_ID_QUESTION, config.getQuestionListValueClosed( ).getId( ) );
        }

        if ( config.getQuestionListLayerCarto( ) != null )
        {
            model.put( MARK_ID_QUESTION_CARTO, config.getQuestionListLayerCarto( ).getId( ) );
        }

        if ( config.getQuestionUnitTree( ) != null )
        {
            model.put( MARK_ID_QUESTION_UNITTREE, config.getQuestionUnitTree( ).getId( ) );
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDisplayTaskInformation( int nIdHistory, HttpServletRequest request, Locale locale, ITask task )
    {
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String doSaveConfig( HttpServletRequest request, Locale locale, ITask task )
    {
        FormsCartoTaskConfig config = getTaskConfigService( ).findByPrimaryKey( task.getId( ) );

        if ( config == null )
        {
            config = new FormsCartoTaskConfig( );
            config.setIdTask( task.getId( ) );
            config.setForm( FormHome.findByPrimaryKey( getIntParameter( request, PARAMETER_FORM ) ) );
            getTaskConfigService( ).create( config );
        }
        else
        {
            processAction( StringUtils.defaultString( request.getParameter( PARAMETER_ACTION ) ), config, request );
            getTaskConfigService( ).update( config );
        }

        return null;
    }

    /**
     * Applies the action of a button of the configuration form
     *
     * @param strAction
     *            the action
     * @param config
     *            the configuration to change
     * @param request
     *            the request
     */
    private void processAction( String strAction, FormsCartoTaskConfig config, HttpServletRequest request )
    {
        if ( strAction.startsWith( ACTION_REMOVE_ASSIGNMENT_PREFIX ) )
        {
            removeAssignment( config, NumberUtils.toInt( strAction.substring( ACTION_REMOVE_ASSIGNMENT_PREFIX.length( ) ), ID_NONE ) );
            return;
        }

        switch( strAction )
        {
            case ACTION_SELECT_FORM:
                EditFormsCartoUnitTreeHome.removeByIdConfig( config.getIdTask( ) );
                config.setForm( FormHome.findByPrimaryKey( getIntParameter( request, PARAMETER_FORM ) ) );
                config.setStep( null );
                resetQuestions( config );
                break;
            case ACTION_SELECT_STEP:
                config.setStep( StepHome.findByPrimaryKey( getIntParameter( request, PARAMETER_STEP ) ) );
                resetQuestions( config );
                break;
            case ACTION_SELECT_QUESTION:
                config.setQuestionListValueClosed( findQuestion( request, PARAMETER_QUESTION ) );
                break;
            case ACTION_SELECT_QUESTION_CARTO:
                config.setQuestionListLayerCarto( findQuestion( request, PARAMETER_QUESTION_CARTO ) );
                break;
            case ACTION_SELECT_QUESTION_UNITTREE:
                config.setQuestionUnitTree( findQuestion( request, PARAMETER_QUESTION_UNITTREE ) );
                break;
            case ACTION_ADD_ASSIGNMENT:
                addAssignment( config, request );
                break;
            default:
                break;
        }
    }

    /**
     * Forgets the questions, which belong to the step chosen before
     *
     * @param config
     *            the configuration
     */
    private void resetQuestions( FormsCartoTaskConfig config )
    {
        config.setQuestionListValueClosed( null );
        config.setQuestionListLayerCarto( null );
        config.setQuestionUnitTree( null );
    }

    /**
     * Adds the assignment of the request, if it is complete
     *
     * @param config
     *            the configuration
     * @param request
     *            the request
     */
    private void addAssignment( FormsCartoTaskConfig config, HttpServletRequest request )
    {
        String strValue = request.getParameter( PARAMETER_VALUE );
        String strDataLayer = request.getParameter( PARAMETER_DATA_LAYER );
        String strUnit = request.getParameter( PARAMETER_UNITTREE );

        if ( StringUtils.isAnyBlank( strValue, strDataLayer, strUnit ) )
        {
            return;
        }

        EditFormsCartoUnitTree assignment = new EditFormsCartoUnitTree( );
        assignment.setIdConfig( config.getIdTask( ) );
        assignment.setFieldValueForms( strValue );
        assignment.setFieldCartoLayer( strDataLayer );
        assignment.setFieldUnittree( strUnit );
        EditFormsCartoUnitTreeHome.create( assignment );
    }

    /**
     * Removes an assignment, only if it belongs to the configuration
     *
     * @param config
     *            the configuration
     * @param nIdAssignment
     *            the assignment id
     */
    private void removeAssignment( FormsCartoTaskConfig config, int nIdAssignment )
    {
        if ( config.getListEditFormsCartoUnitTree( ).stream( ).anyMatch( assignment -> assignment.getId( ) == nIdAssignment ) )
        {
            EditFormsCartoUnitTreeHome.remove( nIdAssignment );
        }
    }

    /**
     * Gets an integer parameter
     *
     * @param request
     *            the request
     * @param strParameter
     *            the parameter name
     * @return the value, or -1 if it is missing or not a number
     */
    private int getIntParameter( HttpServletRequest request, String strParameter )
    {
        return NumberUtils.toInt( request.getParameter( strParameter ), ID_NONE );
    }

    /**
     * Finds the question chosen in the request
     *
     * @param request
     *            the request
     * @param strParameter
     *            the parameter name
     * @return the question, or null if none is chosen
     */
    private Question findQuestion( HttpServletRequest request, String strParameter )
    {
        int nIdQuestion = getIntParameter( request, strParameter );

        return nIdQuestion == ID_NONE ? null : QuestionHome.findByPrimaryKey( nIdQuestion );
    }

    /**
     * Gets the questions of a step
     *
     * @param nIdStep
     *            the step id
     * @param bBackOfficeOnly
     *            true for the questions displayed in back office only, false for the others
     * @return the questions
     */
    private ReferenceList getQuestionReferenceList( int nIdStep, boolean bBackOfficeOnly )
    {
        ReferenceList refList = new ReferenceList( );
        refList.addItem( ID_NONE, StringUtils.EMPTY );

        for ( Question question : QuestionHome.getQuestionsListByStep( nIdStep ) )
        {
            if ( question.getEntry( ).isOnlyDisplayInBack( ) == bBackOfficeOnly )
            {
                refList.addItem( question.getId( ), question.getTitle( ) );
            }
        }

        return refList;
    }

    /**
     * Gets the choices of a question
     *
     * @param question
     *            the question
     * @return the choices
     */
    private ReferenceList getAnswerChoiceReferenceList( Question question )
    {
        ReferenceList refList = new ReferenceList( );
        refList.addItem( StringUtils.EMPTY, StringUtils.EMPTY );

        for ( Field field : getFields( question ) )
        {
            if ( IEntryTypeService.FIELD_ANSWER_CHOICE.equals( field.getCode( ) ) )
            {
                refList.addItem( field.getValue( ), field.getTitle( ) );
            }
        }

        return refList;
    }

    /**
     * Gets the polygon layers of the map of a cartography question
     *
     * @param question
     *            the cartography question
     * @return the layers
     */
    private ReferenceList getDataLayerReferenceList( Question question )
    {
        ReferenceList refList = new ReferenceList( );
        refList.addItem( StringUtils.EMPTY, StringUtils.EMPTY );

        for ( Field field : getFields( question ) )
        {
            if ( IEntryTypeService.FIELD_PROVIDER.equals( field.getCode( ) ) )
            {
                int nIdMap = NumberUtils.toInt( field.getValue( ), ID_NONE );
                List<DataLayer> listDataLayers = new ArrayList<>( DataLayerMapTemplateHome.getDataLayerListByMapTemplateId( nIdMap, true ) );
                listDataLayers.addAll( DataLayerMapTemplateHome.getDataLayerListByMapTemplateId( nIdMap, false ) );

                for ( DataLayer dataLayer : listDataLayers )
                {
                    if ( GEOMETRY_TYPE_POLYGON.equals( dataLayer.getGeometryType( ).getTechnicalName( ) ) )
                    {
                        refList.addItem( dataLayer.getId( ), dataLayer.getTitle( ) );
                    }
                }
            }
        }

        return refList;
    }

    /**
     * Gets the fields of the entry of a question
     *
     * @param question
     *            the question, possibly null
     * @return the fields
     */
    private List<Field> getFields( Question question )
    {
        if ( question == null || question.getEntry( ) == null )
        {
            return new ArrayList<>( );
        }

        return question.getEntry( ).getFields( );
    }
}
