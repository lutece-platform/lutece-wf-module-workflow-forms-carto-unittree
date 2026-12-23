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

package fr.paris.lutece.plugins.workflow.modules.formscarto.business;

import java.util.ArrayList;
import java.util.List;

import fr.paris.lutece.plugins.forms.business.Form;
import fr.paris.lutece.plugins.forms.business.Question;
import fr.paris.lutece.plugins.forms.business.Step;
import fr.paris.lutece.plugins.workflowcore.business.config.TaskConfig;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

/**
 * Configuration of the task that assigns a form response to a unit from its position on the map
 */
@Dependent
@Named( "workflow-formscarto.formsCartoTaskConfig" )
public class FormsCartoTaskConfig extends TaskConfig
{
    private List<EditFormsCartoUnitTree> _listEditFormsCartoUnitTree = new ArrayList<>( );
    private Form _form;
    private Step _step;
    private Question _questionListValueClosed;
    private Question _questionListLayerCarto;
    private Question _questionUnitTree;

    /**
     * @return the assignments: value of the list, layer of the map, unit
     */
    public List<EditFormsCartoUnitTree> getListEditFormsCartoUnitTree( )
    {
        return _listEditFormsCartoUnitTree;
    }

    /**
     * @param listEditFormsCartoUnitTree
     *            the assignments to set
     */
    public void setListEditFormsCartoUnitTree( List<EditFormsCartoUnitTree> listEditFormsCartoUnitTree )
    {
        _listEditFormsCartoUnitTree = listEditFormsCartoUnitTree;
    }

    /**
     * @return the form
     */
    public Form getForm( )
    {
        return _form;
    }

    /**
     * @param form
     *            the form to set
     */
    public void setForm( Form form )
    {
        _form = form;
    }

    /**
     * @return the step
     */
    public Step getStep( )
    {
        return _step;
    }

    /**
     * @param step
     *            the step to set
     */
    public void setStep( Step step )
    {
        _step = step;
    }

    /**
     * @return the question whose answer is a value of a closed list
     */
    public Question getQuestionListValueClosed( )
    {
        return _questionListValueClosed;
    }

    /**
     * @param question
     *            the question to set
     */
    public void setQuestionListValueClosed( Question question )
    {
        _questionListValueClosed = question;
    }

    /**
     * @return the cartography question
     */
    public Question getQuestionListLayerCarto( )
    {
        return _questionListLayerCarto;
    }

    /**
     * @param question
     *            the question to set
     */
    public void setQuestionListLayerCarto( Question question )
    {
        _questionListLayerCarto = question;
    }

    /**
     * @return the question that receives the unit
     */
    public Question getQuestionUnitTree( )
    {
        return _questionUnitTree;
    }

    /**
     * @param question
     *            the question to set
     */
    public void setQuestionUnitTree( Question question )
    {
        _questionUnitTree = question;
    }
}
